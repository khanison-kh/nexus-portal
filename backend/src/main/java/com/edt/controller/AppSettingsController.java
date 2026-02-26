package com.edt.controller;

import com.edt.model.entity.AppSetting;
import com.edt.repository.AppSettingRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost", "http://localhost:80"})
public class AppSettingsController {

    private final AppSettingRepository repo;

    // Clés connues
    public static final String KEY_DEFAULT_PASSWORD     = "default_password";
    public static final String KEY_SCHEDULE_START       = "schedule_start_hour";
    public static final String KEY_SCHEDULE_END         = "schedule_end_hour";
    public static final String KEY_MAX_CONSTRAINTS      = "max_teacher_constraints";

    public AppSettingsController(AppSettingRepository repo) {
        this.repo = repo;
    }

    /** Initialise les valeurs par défaut si elles n'existent pas encore. */
    @PostConstruct
    public void initDefaults() {
        insertIfAbsent(KEY_DEFAULT_PASSWORD, "changeme",
                "Mot de passe attribué aux nouveaux comptes lors de l'import");
        insertIfAbsent(KEY_SCHEDULE_START, "8",
                "Heure de début de l'emploi du temps (ex: 8 = 08h00)");
        insertIfAbsent(KEY_SCHEDULE_END, "20",
                "Heure de fin de l'emploi du temps (ex: 20 = 20h00)");
        insertIfAbsent(KEY_MAX_CONSTRAINTS, "5",
                "Nombre maximum de contraintes qu'un enseignant peut soumettre");
    }

    private void insertIfAbsent(String key, String defaultValue, String description) {
        if (!repo.existsById(key)) {
            repo.save(new AppSetting(key, defaultValue, description));
        }
    }

    // ---------------------------------------------------------------
    // GET /api/settings — Tous les paramètres
    // ---------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<AppSetting>> getAll() {
        return ResponseEntity.ok(repo.findAll());
    }

    // ---------------------------------------------------------------
    // GET /api/settings/{key} — Un paramètre
    // ---------------------------------------------------------------
    @GetMapping("/{key}")
    public ResponseEntity<?> getOne(@PathVariable String key) {
        return repo.findById(key)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ---------------------------------------------------------------
    // PUT /api/settings/{key} — Modifier une valeur
    // ---------------------------------------------------------------
    @PutMapping("/{key}")
    public ResponseEntity<?> update(@PathVariable String key, @RequestBody Map<String, String> body) {
        AppSetting setting = repo.findById(key).orElse(null);
        if (setting == null) return ResponseEntity.notFound().build();

        String newValue = body.get("value");
        if (newValue == null || newValue.isBlank())
            return ResponseEntity.badRequest().body("La valeur ne peut pas être vide.");

        // Validations métier
        if (KEY_SCHEDULE_START.equals(key) || KEY_SCHEDULE_END.equals(key)) {
            try {
                int h = Integer.parseInt(newValue.trim());
                if (h < 0 || h > 23)
                    return ResponseEntity.badRequest().body("L'heure doit être entre 0 et 23.");
            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest().body("Valeur numérique attendue pour l'heure.");
            }
        }
        if (KEY_MAX_CONSTRAINTS.equals(key)) {
            try {
                int n = Integer.parseInt(newValue.trim());
                if (n < 0) return ResponseEntity.badRequest().body("La valeur doit être positive.");
            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest().body("Valeur numérique entière attendue.");
            }
        }

        setting.setValue(newValue.trim());
        return ResponseEntity.ok(repo.save(setting));
    }

    // ---------------------------------------------------------------
    // PUT /api/settings — Modifier plusieurs paramètres d'un coup
    // ---------------------------------------------------------------
    @PutMapping
    public ResponseEntity<?> updateBulk(@RequestBody Map<String, String> updates) {
        updates.forEach((key, value) -> repo.findById(key).ifPresent(s -> {
            s.setValue(value.trim());
            repo.save(s);
        }));
        return ResponseEntity.ok(Map.of("message", "Paramètres mis à jour."));
    }
}
