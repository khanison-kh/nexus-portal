package com.edt.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.edt.dto.RoomDto;
import com.edt.model.entity.Room.Room;
import com.edt.model.entity.Room.RoomType;
import com.edt.repository.RoomRepository;
import com.edt.service.RoomService;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost", "http://localhost:80"})
public class RoomController {

    private final RoomRepository roomRepository;
    private final RoomService roomService;

    public RoomController(RoomRepository roomRepository, RoomService roomService) {
        this.roomRepository = roomRepository;
        this.roomService = roomService;
    }

    // ---------------------------------------------------------------
    // GET /api/rooms — Liste toutes les salles
    // ---------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(roomRepository.findAll());
    }

    @GetMapping("/used-in-timetable")
    public ResponseEntity<List<RoomDto>> getRoomsUsedInTimetable() {
        return ResponseEntity.ok(roomService.getRoomsUsedInTimetable());
    }

    // ---------------------------------------------------------------
    // POST /api/rooms — Créer une salle
    // ---------------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> createRoom(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        if (name == null || name.isBlank())
            return ResponseEntity.badRequest().body("Le nom est obligatoire.");
        if (roomRepository.findByName(name).isPresent())
            return ResponseEntity.badRequest().body("Une salle avec ce nom existe déjà.");

        Room room = new Room();
        room.setName(name.trim());
        room.setCapacity(body.get("capacity") instanceof Integer c ? c : parseInt(body.get("capacity"), 0));
        room.setAdeResourceId(body.get("adeResourceId") instanceof Integer a ? a : parseInt(body.get("adeResourceId"), null));
        room.setType(parseRoomType((String) body.get("type")));
        return ResponseEntity.status(HttpStatus.CREATED).body(roomRepository.save(room));
    }

    // ---------------------------------------------------------------
    // PUT /api/rooms/{id} — Modifier une salle
    // ---------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRoom(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Room room = roomRepository.findById(id).orElse(null);
        if (room == null) return ResponseEntity.notFound().build();

        if (body.containsKey("name")) {
            String newName = ((String) body.get("name")).trim();
            if (!newName.equals(room.getName()) && roomRepository.findByName(newName).isPresent())
                return ResponseEntity.badRequest().body("Ce nom est déjà utilisé.");
            room.setName(newName);
        }
        if (body.containsKey("capacity"))
            room.setCapacity(parseInt(body.get("capacity"), room.getCapacity()));
        if (body.containsKey("adeResourceId"))
            room.setAdeResourceId(parseInt(body.get("adeResourceId"), room.getAdeResourceId()));
        if (body.containsKey("type"))
            room.setType(parseRoomType((String) body.get("type")));

        return ResponseEntity.ok(roomRepository.save(room));
    }

    // ---------------------------------------------------------------
    // DELETE /api/rooms/{id} — Supprimer une salle
    // ---------------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRoom(@PathVariable Long id) {
        if (!roomRepository.existsById(id)) return ResponseEntity.notFound().build();
        roomRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Salle supprimée."));
    }

    // ---------------------------------------------------------------
    // POST /api/rooms/import — Import CSV/TXT
    // Format: nom;capacite;type;numeroADE
    // ---------------------------------------------------------------
    @PostMapping("/import")
    public ResponseEntity<?> importRooms(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) return ResponseEntity.badRequest().body("Le fichier est vide.");
        int created = 0, skipped = 0, errors = 0;
        List<String> errorMessages = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isBlank() || line.toLowerCase().startsWith("nom")) continue;
                String[] p = line.split(";", -1);
                if (p.length < 2) {
                    errors++;
                    errorMessages.add("Ligne " + lineNum + ": format invalide");
                    continue;
                }
                String name = p[0].trim();
                if (name.isBlank()) { errors++; errorMessages.add("Ligne " + lineNum + ": nom vide"); continue; }
                if (roomRepository.findByName(name).isPresent()) { skipped++; continue; }

                Room room = new Room();
                room.setName(name);
                room.setCapacity(p.length > 1 ? parseInt(p[1].trim(), 0) : 0);
                room.setType(p.length > 2 ? parseRoomType(p[2].trim()) : RoomType.STANDARD);
                room.setAdeResourceId(p.length > 3 && !p[3].trim().isEmpty() ? parseInt(p[3].trim(), null) : null);
                roomRepository.save(room);
                created++;
            }
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Erreur de lecture: " + e.getMessage());
        }

        return ResponseEntity.ok(Map.of(
                "created", created, "skipped", skipped,
                "errors", errors, "errorMessages", errorMessages));
    }

    // ---------------------------------------------------------------
    // GET /api/rooms/export — Export CSV
    // ---------------------------------------------------------------
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportRooms() {
        StringBuilder sb = new StringBuilder("nom;capacite;type;numeroADE\n");
                roomRepository.findAll().forEach(r ->
                        sb.append(nvl(r.getName())).append(";")
                            .append(r.getCapacity()).append(";")
                            .append(r.getType() != null ? r.getType().name() : "").append(";")
                            .append(r.getAdeResourceId() != null ? r.getAdeResourceId() : "").append("\n")
                );
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"rooms_export.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------
    private static RoomType parseRoomType(String s) {
        if (s == null || s.isBlank()) return RoomType.STANDARD;
        try { return RoomType.valueOf(s.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { return RoomType.STANDARD; }
    }

    private static Integer parseInt(Object val, Integer fallback) {
        if (val == null) return fallback;
        try { return Integer.parseInt(val.toString()); }
        catch (NumberFormatException e) { return fallback; }
    }

    private static String nvl(String s) { return s != null ? s : ""; }
}
