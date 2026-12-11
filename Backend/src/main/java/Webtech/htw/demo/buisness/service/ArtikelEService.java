package Webtech.htw.demo.buisness.service;


import Webtech.htw.demo.persistence.entity.ArtikelE;
import Webtech.htw.demo.persistence.repo.ArtikelERepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ArtikelEService {

    @Autowired
    ArtikelERepo repo;

    public ArtikelE save(ArtikelE artikel){
       // ArtikelDTO -> ArtikelE
        return repo.save(artikel);
    }

    public ArtikelE get(Long id){
        return repo.findById(id).orElseThrow(() -> new RuntimeException());
    }
    public List<ArtikelE> getAll(){
        List<ArtikelE> alle = new ArrayList<>();
        for (ArtikelE artikel : repo.findAll()){
            alle.add(artikel);
        }
        return alle;}
}
