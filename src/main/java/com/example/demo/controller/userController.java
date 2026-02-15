package com.example.demo.controller;

import com.example.demo.dto.userDto;
import com.example.demo.entity.userEntity;
import com.example.demo.entity.userSqlEntity;
import com.example.demo.entity.addressSqlEntity;
import com.example.demo.service.ImageService;
import com.example.demo.service.userService;
import com.example.demo.service.userServiceSQL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
public class userController {

    private static final Logger log = LoggerFactory.getLogger(userController.class);
    @Autowired
    private userService userServ;

    @Autowired
    private userServiceSQL userServSQL;

    @Autowired
    private ImageService copyservice;

    @CrossOrigin
    @PostMapping(path = "/saveUser")
    public Boolean saveUser(@RequestBody userEntity user) {
        log.info("saving mongo user");
        userServ.saveUser(user);
        return true;
    }

    @CrossOrigin
    @GetMapping(path = "/getUsers")
    public java.util.List<userEntity> getUsers(){
        log.info("getting mongo users");

        return userServ.getUsers();
    }

//    @CrossOrigin
//    @PostMapping(path = "/saveUserSql")
//    public Boolean saveUserSQL(@RequestBody userDto user) {
//        log.info("saving mysql user");
//        userServSQL.saveUser(user);
//        log.info("${}", user.getAge());
//        return true;
//    }
//
//    @CrossOrigin
//    @GetMapping(path = "/getUsersSql")
//    public java.util.List<userSqlEntity> getUsersSql(){
//        log.info("getting mysql users");
//        return userServSQL.getUsers();
//    }

//    @CrossOrigin
//    @GetMapping(path = "/getLast3Order")
//    public java.util.List<addressSqlEntity> getLast3Order(){
//        log.info("getting mysql users");
//        return userServSQL.getUsersAddress();
//    }

    @CrossOrigin
    @DeleteMapping(path = "/deleteUser/{id}")
    public Boolean deleteUser(@PathVariable String id) {
        return userServ.deleteUser(id);
    }
//
//    @CrossOrigin
//    @DeleteMapping(path = "/deleteUserSql/{id}")
//    public Boolean deleteUserSql (@PathVariable String id) {
//        return userServSQL.deleteUserSql(id);
//    }

    @CrossOrigin
    @PostMapping(value = "/mergeimage", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> mergeImages(
            @RequestPart(value = "bg", required = false) MultipartFile[] bgFile,
            @RequestParam(value = "largePizza", required = false) String[] large_pizzas,
            @RequestParam(value = "mediumPizza", required = false) String[] medium_pizzas,
            @RequestParam(value = "regularPizza", required = false) String[] regular_pizzas,
            @RequestParam(value = "beverage", required = false) String[] beverage,
            @RequestParam(value = "parcel", required = false) String[] parcel,
            @RequestParam(value = "bread", required = false) String[] bread
            ) throws Exception {

        log.info("service entered");
        return copyservice.getImage(large_pizzas, medium_pizzas, regular_pizzas,
                beverage, parcel, bread);
    }

}
