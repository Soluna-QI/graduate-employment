package com.employment.service;

import com.employment.entity.Company;
import com.employment.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    @Autowired
    private CompanyRepository companyRepository;

    // 企业注册
    public Company register(Company company) {
        Optional<Company> existingCompany = companyRepository.findByUsername(company.getUsername());
        if (existingCompany.isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        return companyRepository.save(company);
    }

    // 企业登录
    public Company login(String username, String password) {
        Optional<Company> company = companyRepository.findByUsername(username);
        if (company.isEmpty()) {
            throw new RuntimeException("用户名不存在");
        }
        if (!company.get().getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }
        return company.get();
    }

    // 根据ID获取企业信息
    public Company getCompanyById(Integer id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("企业不存在"));
    }

    // 更新企业信息
    public Company updateCompany(Integer id, Company company) {
        Company existingCompany = getCompanyById(id);
        if (company.getCompanyName() != null) existingCompany.setCompanyName(company.getCompanyName());
        if (company.getPassword() != null) existingCompany.setPassword(company.getPassword());
        if (company.getContactPerson() != null) existingCompany.setContactPerson(company.getContactPerson());
        if (company.getPhone() != null) existingCompany.setPhone(company.getPhone());
        if (company.getEmail() != null) existingCompany.setEmail(company.getEmail());
        if (company.getAddress() != null) existingCompany.setAddress(company.getAddress());
        if (company.getDescription() != null) existingCompany.setDescription(company.getDescription());
        if (company.getLogo() != null) existingCompany.setLogo(company.getLogo());
        if (company.getStatus() != null) existingCompany.setStatus(company.getStatus());
        return companyRepository.save(existingCompany);
    }

    // 获取所有企业
    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    // 获取待审核企业
    public List<Company> getPendingAudit() {
        return companyRepository.findByAuditStatus(0);
    }

    // 审核企业
    public Company auditCompany(Integer id, Integer auditStatus, String auditRemark) {
        Company company = getCompanyById(id);
        company.setAuditStatus(auditStatus);
        if (auditRemark != null) {
            company.setAuditRemark(auditRemark);
        }
        // 审核通过后自动启用账号
        if (auditStatus == 1) {
            company.setStatus(1);
        }
        return companyRepository.save(company);
    }
}
