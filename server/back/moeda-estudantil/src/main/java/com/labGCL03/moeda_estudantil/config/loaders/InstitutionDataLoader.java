package com.labGCL03.moeda_estudantil.config.loaders;

import com.labGCL03.moeda_estudantil.entities.Institution;
import com.labGCL03.moeda_estudantil.repositories.InstitutionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Responsável por carregar dados iniciais de instituições de ensino.
 * Aplicação do princípio Single Responsibility: esta classe tem uma única
 * responsabilidade - gerenciar o carregamento de instituições.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class InstitutionDataLoader {

    private final InstitutionRepository institutionRepository;

    /**
     * Carrega instituições de ensino no banco de dados se não existirem.
     */
    public void loadInstitutions() {
        long count = institutionRepository.count();
        
        if (count == 0) {
            log.info("Nenhuma instituição encontrada. Iniciando carga de dados...");
            
            createPucMinas();
            createUfmg();
            createUsp();
            createUnicamp();
            createOtherInstitutions();
            
            log.info("Carga de instituições concluída! {} instituições cadastradas.", institutionRepository.count());
        } else {
            log.info("Instituições já cadastradas no sistema. Total: {}", count);
        }
    }

    private void createPucMinas() {
        Institution pucMinas = new Institution();
        pucMinas.setName("Pontifícia Universidade Católica de Minas Gerais (PUC Minas)");
        pucMinas.setAvailableCourses(Arrays.asList(
            "Engenharia de Software",
            "Ciência da Computação",
            "Sistemas de Informação",
            "Engenharia Civil",
            "Engenharia Elétrica",
            "Engenharia Mecânica",
            "Administração",
            "Direito",
            "Medicina",
            "Psicologia"
        ));
        pucMinas.setCreatedAt(LocalDateTime.now());
        institutionRepository.save(pucMinas);
    }

    private void createUfmg() {
        Institution ufmg = new Institution();
        ufmg.setName("Universidade Federal de Minas Gerais (UFMG)");
        ufmg.setAvailableCourses(Arrays.asList(
            "Ciência da Computação",
            "Engenharia de Produção",
            "Engenharia Química",
            "Medicina",
            "Odontologia",
            "Farmácia",
            "Economia",
            "Arquitetura e Urbanismo"
        ));
        ufmg.setCreatedAt(LocalDateTime.now());
        institutionRepository.save(ufmg);
    }

    private void createUsp() {
        Institution usp = new Institution();
        usp.setName("Universidade de São Paulo (USP)");
        usp.setAvailableCourses(Arrays.asList(
            "Engenharia de Computação",
            "Ciência da Computação",
            "Matemática",
            "Física",
            "Química",
            "Medicina",
            "Direito",
            "Administração",
            "Economia"
        ));
        usp.setCreatedAt(LocalDateTime.now());
        institutionRepository.save(usp);
    }

    private void createUnicamp() {
        Institution unicamp = new Institution();
        unicamp.setName("Universidade Estadual de Campinas (UNICAMP)");
        unicamp.setAvailableCourses(Arrays.asList(
            "Engenharia da Computação",
            "Ciência da Computação",
            "Engenharia Elétrica",
            "Engenharia Civil",
            "Física",
            "Matemática",
            "Medicina"
        ));
        unicamp.setCreatedAt(LocalDateTime.now());
        institutionRepository.save(unicamp);
    }

    private void createOtherInstitutions() {
        List<String> defaultCourses = Arrays.asList(
            "Administração",
            "Ciência da Computação",
            "Direito",
            "Engenharia Civil",
            "Engenharia de Software",
            "Medicina",
            "Psicologia"
        );
        
        String[] otherInstitutions = {
            "Universidade Federal de São Paulo (UNIFESP)",
            "Universidade Federal do Rio de Janeiro (UFRJ)",
            "Universidade de Brasília (UnB)",
            "Universidade Federal do Rio Grande do Sul (UFRGS)",
            "Universidade Federal de Santa Catarina (UFSC)",
            "Universidade Federal do Paraná (UFPR)"
        };
        
        for (String name : otherInstitutions) {
            Institution institution = new Institution();
            institution.setName(name);
            institution.setAvailableCourses(defaultCourses);
            institution.setCreatedAt(LocalDateTime.now());
            institutionRepository.save(institution);
            log.info("Instituição cadastrada: {}", name);
        }
    }
}
