package com.example.chatservice.services;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RuleBasedService {
    private final Map<List<String>, String> rules = new HashMap<>();

    public RuleBasedService() {
        rules.put(List.of("hello", "salut"),
                "Salut! Cu ce te pot ajuta astăzi?");

        rules.put(List.of("consumption", "energie", "consum"),
                "Îți poți verifica consumul în timp real în pagina Historical Energy Consumption.");

        rules.put(List.of("parola", "password", "resetare", "reset"),
                "Pentru a-ți reseta parola, trebuie sa ceri ajutorul administratorlui.");

        rules.put(List.of("nu merge", "nu functioneaza", "offline"),
                "Te rog să repornești dispozitivul și să verifici conexiunea la internet.");

        rules.put(List.of("adauga device", "add device"),
                "Pentru a adăuga un nou dispozitiv, doar adminul are acest drept.");

        rules.put(List.of("overconsumption", "supraconsum", "alerta", "alert"),
                "O alertă de supraconsum este generată atunci când consumul depășește pragul setat.");

        rules.put(List.of("ajutor", "help"),
                "Echipa noastră de suport este disponibilă 24/7. Cu ce te putem ajuta?");

        rules.put(List.of("admin", "administrator"),
                "Pentru a comunica cu administratorul ai la dispozitie un chat, unde poate fi contactat.");

        rules.put(List.of("nu ma pot loga", "problema logare"),
                "Te rog verifică adresa de email și conexiunea la internet.");

        rules.put(List.of("eroare", "bug", "problemă"),
                "Mulțumim pentru raportare! Ne poți descrie mai detaliat ce s-a întâmplat?");
    }

    public String matchRule(String message) {
        String lowercase = message.toLowerCase();
        for (var entry : rules.entrySet()) {
            for (String keyword : entry.getKey()) {
                if (lowercase.contains(keyword)) {
                    return entry.getValue();
                }
            }
        }
        return null;
    }
}