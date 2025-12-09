package com.labGCL03.moeda_estudantil.config.loaders;

import com.labGCL03.moeda_estudantil.entities.Institution;
import com.labGCL03.moeda_estudantil.entities.Student;
import com.labGCL03.moeda_estudantil.enums.Role;
import com.labGCL03.moeda_estudantil.repositories.InstitutionRepository;
import com.labGCL03.moeda_estudantil.repositories.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Responsável por carregar dados iniciais de alunos.
 * Aplicação do princípio Single Responsibility: esta classe tem uma única
 * responsabilidade - gerenciar o carregamento de alunos.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class StudentDataLoader {

    private final StudentRepository studentRepository;
    private final InstitutionRepository institutionRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Carrega alunos no banco de dados se não existirem.
     */
    public void loadStudents() {
        if (studentRepository.count() == 0) {
            log.info("Nenhum aluno encontrado. Criando alunos de teste...");
            
            List<Institution> institutions = institutionRepository.findAll();
            if (institutions.isEmpty()) {
                log.error("ERRO: Não há instituições cadastradas. Não é possível criar alunos.");
                return;
            }
            
            Institution pucMinas = findInstitutionByName(institutions, 
                "Pontifícia Universidade Católica de Minas Gerais (PUC Minas)");
            Institution ufmg = findInstitutionByName(institutions, 
                "Universidade Federal de Minas Gerais (UFMG)");

            createStudent("Carlos José Gomes", "carlos.aluno@pucminas.br", "11111111191", 
                "MG-11.111.111", "Rua dos Testes, 100", "Engenharia de Software", pucMinas, 500);
            createStudent("Maria Oliveira", "maria.oliveira@ufmg.br", "22222222292", 
                "MG-22.222.222", "Av. Teste, 200", "Ciência da Computação", ufmg, 300);
            createStudent("Vitor Astolfi", "vitor.astolfi@pucminas.br", "33333333393", 
                "MG-33.333.333", "Rua Principal, 300", "Sistemas de Informação", pucMinas, 100);
        } else {
            log.info("Alunos já cadastrados no sistema. Total: {}", studentRepository.count());
        }
    }

    private Institution findInstitutionByName(List<Institution> institutions, String name) {
        return institutions.stream()
            .filter(inst -> name.equals(inst.getName()))
            .findFirst()
            .orElse(institutions.get(0));
    }

    private void createStudent(String name, String email, String cpf, String rg,
                              String address, String course, Institution institution, int balance) {
        Student student = new Student();
        student.setName(name);
        student.setEmail(email);
        student.setPassword(passwordEncoder.encode("123456"));
        student.setCpf(cpf);
        student.setRg(rg);
        student.setAddress(address);
        student.setCourse(course);
        student.setInstitution(institution);
        student.setRole(Role.STUDENT);
        student.setCoinBalance(balance);
        studentRepository.save(student);
        
        log.info("✓ Aluno criado: {} ({} - {}) - {} moedas - Login: {} / Senha: 123456", 
            name, institution.getName(), course, balance, email);
    }
}
