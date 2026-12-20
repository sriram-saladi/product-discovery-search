
package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/search")
public class AutocompleteController {

    private final TrieService trieService;

    public AutocompleteController(TrieService trieService) {
        this.trieService = trieService;
    }

    @GetMapping("/autocomplete")
    public List<String> autocomplete(@RequestParam String q) {
        return trieService.autocomplete(q);
    }
}
