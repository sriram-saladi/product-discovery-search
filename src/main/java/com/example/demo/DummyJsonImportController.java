
package com.example.demo;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/import")
public class DummyJsonImportController {

    private final DummyJsonImportService importService;

    public DummyJsonImportController(
            DummyJsonImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/dummyjson")
    public Map<String, Object> importDummyJsonProducts() {

        int importedCount = importService.importProducts();

        return Map.of(
                "message", "Products imported successfully",
                "importedCount", importedCount
        );
    }
}
