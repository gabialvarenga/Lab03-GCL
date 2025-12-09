package com.labGCL03.moeda_estudantil.config.loaders;

import com.labGCL03.moeda_estudantil.entities.Institution;
import com.labGCL03.moeda_estudantil.entities.Teacher;
import com.labGCL03.moeda_estudantil.enums.Role;
import com.labGCL03.moeda_estudantil.repositories.InstitutionRepository;
import com.labGCL03.moeda_estudantil.repositories.TeacherRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Responsável por carregar dados iniciais de professores.
 * Aplicação do princípio Single Responsibility: esta classe tem uma única
 * responsabilidade - gerenciar o carregamento de professores.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TeacherDataLoader {

    private final TeacherRepository teacherRepository;
    private final InstitutionRepository institutionRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Carrega professores no banco de dados se não existirem.
     */
    public void loadTeachers() {
        if (teacherRepository.count() == 0) {
            log.info("Nenhum professor encontrado. Criando professores de teste...");
            
            List<Institution> institutions = institutionRepository.findAll();
            if (institutions.isEmpty()) {
                log.error("ERRO: Não há instituições cadastradas. Não é possível criar professores.");
                return;
            }
            
            Institution pucMinas = findInstitutionByName(institutions, 
                "Pontifícia Universidade Católica de Minas Gerais (PUC Minas)");
            Institution ufmg = findInstitutionByName(institutions, 
                "Universidade Federal de Minas Gerais (UFMG)");

            createTeacher("João Silva", "professor.joao@pucminas.br", "44444444491", 
                "Departamento de Engenharia de Software", pucMinas, 1000);
            createTeacher("Maria Santos", "professora.maria@ufmg.br", "55555555591", 
                "Departamento de Ciência da Computação", ufmg, 500);
            createTeacher("Pedro Costa", "professor.pedro@pucminas.br", "66666666691", 
                "Departamento de Sistemas de Informação", pucMinas, 100);
        } else {
            log.info("Professores já cadastrados no sistema. Total: {}", teacherRepository.count());
        }
    }

    private Institution findInstitutionByName(List<Institution> institutions, String name) {
        return institutions.stream()
            .filter(inst -> name.equals(inst.getName()))
            .findFirst()
            .orElse(institutions.get(0));
    }

    private void createTeacher(String name, String email, String cpf, 
                              String department, Institution institution, int balance) {
        Teacher teacher = new Teacher();
        teacher.setName(name);
        teacher.setEmail(email);
        teacher.setPassword(passwordEncoder.encode("123456"));
        teacher.setCpf(cpf);
        teacher.setDepartment(department);
        teacher.setInstitution(institution);
        teacher.setRole(Role.TEACHER);
        teacher.setCurrentBalance(balance);
        teacherRepository.save(teacher);
        
        log.info("✓ Professor criado: {} ({}) - {} moedas - Login: {} / Senha: 123456", 
            name, institution.getName(), balance, email);
    }
}
