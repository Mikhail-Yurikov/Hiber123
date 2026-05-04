package com.example.hiber123;

import jakarta.annotation.security.RolesAllowed;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/persons")
public class PersonController {

    private final PersonRepository personRepository;

    public PersonController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @GetMapping()
    @Secured("ROLE_READ")
    public String hello() {
        return "Привет всем не авторизованным!";
    }

    // CRUD операции
    @GetMapping("/{name}/{surname}/{age}")
    @RolesAllowed("ROLE_WRITE")
    public ResponseEntity<Person> getPersonById(
            @PathVariable String name,
            @PathVariable String surname,
            @PathVariable Integer age) {
        PersonId personId = new PersonId(name, surname, age);
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new RuntimeException("Person not found"));
        return ResponseEntity.ok(person);
    }

    @PostMapping("/create")
    public ResponseEntity<Person> createPerson(@RequestBody Person person) {
        Person savedPerson = personRepository.save(person);
        return ResponseEntity.status(201).body(savedPerson);
    }

    @PutMapping("/update/{name}/{surname}/{age}")
    public ResponseEntity<Person> updatePerson(
            @PathVariable String name,
            @PathVariable String surname,
            @PathVariable Integer age,
            @RequestBody Person personDetails) {
        PersonId personId = new PersonId(name, surname, age);
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new RuntimeException("Person not found"));

        person.setPhoneNumber(personDetails.getPhoneNumber());
        person.setCity(personDetails.getCity());

        Person updatedPerson = personRepository.save(person);
        return ResponseEntity.ok(updatedPerson);
    }

    @DeleteMapping("/delete/{name}/{surname}/{age}")
    public ResponseEntity<Void> deletePerson(
            @PathVariable String name,
            @PathVariable String surname,
            @PathVariable Integer age) {
        PersonId personId = new PersonId(name, surname, age);
        personRepository.deleteById(personId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-city")
    @PreAuthorize("hasRole('ROLE_WRITE') or hasRole('ROLE_DELETE')")
    public ResponseEntity<List<Person>> getPersonsByCity(@RequestParam String city) {
        List<Person> persons = personRepository.findByCity(city);
        return ResponseEntity.ok(persons);
    }

    @GetMapping("/age-less-than")
    public ResponseEntity<List<Person>> getPersonsAgeLessThan(@RequestParam Integer age) {
        List<Person> persons = personRepository.findByAgeLessThanOrderByAgeAsc(age);
        return ResponseEntity.ok(persons);
    }

    @GetMapping("/by-name-and-surname")
    @PreAuthorize("#name == authentication.principal.username")
    public ResponseEntity<Optional<Person>> getPersonByNameAndSurname(
            @RequestParam String name,
            @RequestParam String surname) {
        Optional<Person> person = personRepository.findByNameAndSurname(name, surname);
        return ResponseEntity.ok(person);
    }
}