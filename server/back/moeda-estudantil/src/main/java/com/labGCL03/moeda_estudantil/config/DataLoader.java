package com.labGCL03.moeda_estudantil.config;

import com.labGCL03.moeda_estudantil.config.loaders.CompanyDataLoader;
import com.labGCL03.moeda_estudantil.config.loaders.InstitutionDataLoader;
import com.labGCL03.moeda_estudantil.config.loaders.StudentDataLoader;
import com.labGCL03.moeda_estudantil.config.loaders.TeacherDataLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Coordenador principal para carregamento de dados iniciais do sistema.
 * 
 * Refatorado para aplicar o princípio Single Responsibility (SOLID):
 * - Esta classe apenas coordena a ordem de execução dos loaders
 * - Cada tipo de entidade tem seu próprio loader especializado
 * - Facilita testes, manutenção e evolução independente de cada loader
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final InstitutionDataLoader institutionDataLoader;
    private final CompanyDataLoader companyDataLoader;
    private final TeacherDataLoader teacherDataLoader;
    private final StudentDataLoader studentDataLoader;

    @Override
    public void run(String... args) {
        log.info("=== Iniciando carregamento de dados iniciais ===");
        
        // A ordem é importante: instituições devem ser carregadas primeiro
        // pois professores e alunos dependem delas
        institutionDataLoader.loadInstitutions();
        companyDataLoader.loadCompanies();
        teacherDataLoader.loadTeachers();
        studentDataLoader.loadStudents();
        
        log.info("=== Carregamento de dados concluído ===");
    }
}
