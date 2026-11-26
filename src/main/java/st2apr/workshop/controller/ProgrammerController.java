package st2apr.workshop.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import st2apr.workshop.model.Programmer;
import st2apr.workshop.service.ProgrammerService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/programmers")
public class ProgrammerController {

    private final ProgrammerService programmerService;

    public ProgrammerController(ProgrammerService programmerService) {
        this.programmerService = programmerService;
    }

    @GetMapping
    public List<Programmer> getProgrammers() {
        return programmerService.getAllProgrammers();
    }

    @GetMapping("/{id}")
    public Programmer getProgrammer(@PathVariable("id") Long idPr) {
        return programmerService.getProgrammer(idPr);
    }

    @PostMapping
    public ResponseEntity<Programmer> createProgrammer(@Valid @RequestBody Programmer programmer) {
        Programmer PrToBecreated = programmerService.createProgrammer(programmer);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(PrToBecreated.getId())
                .toUri();
        return ResponseEntity.created(location).body(PrToBecreated);
    }

    @PutMapping("/{id}")
    public Programmer updateProgrammer(@PathVariable Long id,
                                       @Valid @RequestBody Programmer programmer) {
        return programmerService.updateProgrammer(id, programmer);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProgrammer(@PathVariable("id") Long idPr) {
        programmerService.deleteProgrammer(idPr);
    }
}