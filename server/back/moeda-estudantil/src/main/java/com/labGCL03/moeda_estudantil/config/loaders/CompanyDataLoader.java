package com.labGCL03.moeda_estudantil.config.loaders;

import com.labGCL03.moeda_estudantil.entities.Company;
import com.labGCL03.moeda_estudantil.enums.Role;
import com.labGCL03.moeda_estudantil.repositories.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Responsável por carregar dados iniciais de empresas parceiras.
 * Aplicação do princípio Single Responsibility: esta classe tem uma única
 * responsabilidade - gerenciar o carregamento de empresas.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CompanyDataLoader {

    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Carrega empresas no banco de dados se não existirem.
     */
    public void loadCompanies() {
        if (companyRepository.count() == 0) {
            log.info("Nenhuma empresa encontrada. Criando empresa de teste...");

            Company company = new Company();
            company.setName("Empresa Demo");
            company.setEmail("empresa.demo@test.com");
            company.setPassword(passwordEncoder.encode("123456"));
            company.setCnpj("12.345.678/0001-90");
            company.setAddress("Av. Demo, 100");
            company.setRole(Role.COMPANY);

            companyRepository.save(company);
            log.info("✓ Empresa criada: {} - Login: {} / Senha: 123456", 
                company.getName(), company.getEmail());
        } else {
            log.info("Empresas já cadastradas no sistema. Total: {}", companyRepository.count());
        }
    }
}
