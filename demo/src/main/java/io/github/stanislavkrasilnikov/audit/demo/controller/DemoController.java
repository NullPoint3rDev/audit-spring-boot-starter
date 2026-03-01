package io.github.stanislavkrasilnikov.audit.demo.controller;

import io.github.stanislavkrasilnikov.audit.Audited;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class DemoController {

    @Audited(action = "CREATE_ORDER", entityType = "Order", entityIdParameter = "orderId")
    @PostMapping("/{orderId}")
    public ResponseEntity<String> create(@PathVariable String orderId, @RequestBody(required = false) String body) {
        return ResponseEntity.ok("created " + orderId);
    }

    @Audited(action = "GET_ORDER", entityType = "Order", entityIdParameter = "orderId")
    @GetMapping("/{orderId}")
    public ResponseEntity<String> get(@PathVariable String orderId) {
        return ResponseEntity.ok("order-" + orderId);
    }
}
