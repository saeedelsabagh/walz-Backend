package com.walz.store.order;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/customers")
public class CustomerDirectoryController {
 private final CustomerDirectoryService directory;
 public CustomerDirectoryController(CustomerDirectoryService directory){this.directory=directory;}
 @GetMapping public List<CustomerDirectoryService.CustomerSummary> search(@RequestParam(defaultValue="") String search){return directory.search(search);}
}
