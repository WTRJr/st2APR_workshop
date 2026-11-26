package st2apr.workshop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import st2apr.workshop.exception.ProgrammerNotFoundException;
import st2apr.workshop.model.Programmer;
import st2apr.workshop.repository.ProgrammerRepository;

import java.util.List;

@Service
public class ProgrammerService {

    private final ProgrammerRepository programmerRepository;

    public ProgrammerService(ProgrammerRepository programmerRepository) {
        this.programmerRepository = programmerRepository;
    }

    @Transactional(readOnly = true)
    public List<Programmer> getAllProgrammers() {
        return programmerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Programmer getProgrammer(Long id) {
        return programmerRepository.findById(id)
                .orElseThrow(() -> new ProgrammerNotFoundException(id));
    }

    @Transactional
    public Programmer createProgrammer(Programmer programmer) {
        programmer.setId(null); // the database generates the id
        return programmerRepository.save(programmer);
    }

    @Transactional
    public Programmer updateProgrammer(Long id, Programmer newData) {
        Programmer existing = getProgrammer(id);
        existing.setLastName(newData.getLastName());
        existing.setFirstName(newData.getFirstName());
        existing.setAddress(newData.getAddress());
        existing.setExpertiseLanguage(newData.getExpertiseLanguage());
        existing.setFavoriteBook(newData.getFavoriteBook());
        existing.setSalary(newData.getSalary());
        return existing; // flushed at commit (dirty checking)
    }

    @Transactional
    public void deleteProgrammer(Long id) {
        if (!programmerRepository.existsById(id)) {
            throw new ProgrammerNotFoundException(id);
        }
        programmerRepository.deleteById(id);
    }
}