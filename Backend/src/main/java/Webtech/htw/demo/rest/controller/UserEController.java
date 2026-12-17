package Webtech.htw.demo.rest.controller;

import Webtech.htw.demo.buisness.service.UserEService;
import Webtech.htw.demo.persistence.entity.UserE;
import Webtech.htw.demo.rest.model.UserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserEController {
    @Autowired
    UserEService service;

    Logger L = LoggerFactory.getLogger(UserEController.class);;
//!!!!
    @PostMapping("/UserE")
    public UserE createUserE(@RequestBody UserE user){
        L.info("Ein User wird hinzugefügt");
        return service.save(user);
    }

    @GetMapping("/user/{id}")
    public UserE getUserE(@PathVariable String id){
        L.info(" user wird geholt, id:" + id);
        Long userId = Long.parseLong(id);
        return service.get(userId);
    }
}
