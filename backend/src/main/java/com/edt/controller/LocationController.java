package com.edt.controller;

import com.edt.model.entity.location.Location;
import com.edt.model.entity.location.Location.RoomType;
import com.edt.repository.LocationRepository;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost", "http://localhost:80"})
public class LocationController {

    private final LocationRepository locationRepository;

    public LocationController(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    // ---------------------------------------------------------------
    // GET /api/rooms — Liste toutes les salles
    // ---------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<Location>> getAllRooms() {
        return ResponseEntity.ok(locationRepository.findAll());
    }

    // ---------------------------------------------------------------
    // POST /api/rooms — Créer une salle
    // ---------------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> createRoom(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        if (name == null || name.isBlank())
            return ResponseEntity.badRequest().body("Le nom est obligatoire.");
        if (locationRepository.findByName(name).isPresent())
            return ResponseEntity.badRequest().body("Une salle avec ce nom existe déjà.");

        Location room = new Location();
        room.setName(name.trim());
        room.setCapacity(body.get("capacity") instanceof Integer c ? c : parseInt(body.get("capacity"), 0));
        room.setAdeResourceId(body.get("adeResourceId") instanceof Integer a ? a : parseInt(body.get("adeResourceId"), null));
        room.setType(parseRoomType((String) body.get("type")));
        return ResponseEntity.status(HttpStatus.CREATED).body(locationRepository.save(room));
    }

    // ---------------------------------------------------------------
    // PUT /api/rooms/{id} — Modifier une salle
    // ---------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRoom(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Location room = locationRepository.findById(id).orElse(null);
        if (room == null) return ResponseEntity.notFound().build();

        if (body.containsKey("name")) {
            String newName = ((String) body.get("name")).trim();
            if (!newName.equals(room.getName()) && locationRepository.findByName(newName).isPresent())
                return ResponseEntity.badRequest().body("Ce nom est déjà utilisé.");
            room.setName(newName);
        }
        if (body.containsKey("capacity"))
            room.setCapacity(parseInt(body.get("capacity"), room.getCapacity()));
        if (body.containsKey("adeResourceId"))
            room.setAdeResourceId(parseInt(body.get("adeResourceId"), room.getAdeResourceId()));
        if (body.containsKey("type"))
            room.setType(parseRoomType((String) body.get("type")));

        return ResponseEntity.ok(locationRepository.save(room));
    }

    // ---------------------------------------------------------------
    // DELETE /api/rooms/{id} — Supprimer une salle
    // ---------------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRoom(@PathVariable Long id) {
        if (!locationRepository.existsById(id)) return ResponseEntity.notFound().build();
        locationRepository.deleteById(id);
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
                if (locationRepository.findByName(name).isPresent()) { skipped++; continue; }

                Location room = new Location();
                room.setName(name);
                room.setCapacity(p.length > 1 ? parseInt(p[1].trim(), 0) : 0);
                room.setType(p.length > 2 ? parseRoomType(p[2].trim()) : RoomType.STANDARD);
                room.setAdeResourceId(p.length > 3 && !p[3].trim().isEmpty() ? parseInt(p[3].trim(), null) : null);
                locationRepository.save(room);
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
        locationRepository.findAll().forEach(r ->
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
