package com.employment.service;

import com.employment.entity.Company;
import com.employment.repository.CompanyRepository;
import com.employment.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PasswordUtil passwordUtil;

    public Company register(Company company) {
        Optional<Company> existingCompany = companyRepository.findByUsername(company.getUsername());
        if (existingCompany.isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        company.setPassword(passwordUtil.encode(company.getPassword()));
        if (company.getAuditStatus() == null) {
            company.setAuditStatus(0);
        }
        if (company.getStatus() == null) {
            company.setStatus(1);
        }
        return companyRepository.save(company);
    }

    public Company login(String username, String password) {
        Company company = companyRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户名不存在"));
        if (Integer.valueOf(0).equals(company.getStatus())) {
            throw new RuntimeException("该企业账号已被禁用，请联系管理员");
        }
        if (!passwordUtil.matches(password, company.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        if (passwordUtil.needsUpgrade(company.getPassword())) {
            company.setPassword(passwordUtil.encode(password));
            companyRepository.save(company);
        }
        return company;
    }

    public Company getCompanyById(Integer id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("企业不存在"));
    }

    public Company updateCompany(Integer id, Company company) {
        Company existingCompany = getCompanyById(id);
        if (company.getCompanyName() != null) existingCompany.setCompanyName(company.getCompanyName());
        if (StringUtils.hasText(company.getPassword())) {
            existingCompany.setPassword(passwordUtil.encode(company.getPassword()));
        }
        if (company.getContactPerson() != null) existingCompany.setContactPerson(company.getContactPerson());
        if (company.getPhone() != null) existingCompany.setPhone(company.getPhone());
        if (company.getEmail() != null) existingCompany.setEmail(company.getEmail());
        if (company.getAddress() != null) existingCompany.setAddress(company.getAddress());
        if (company.getDescription() != null) existingCompany.setDescription(company.getDescription());
        if (company.getLogo() != null) existingCompany.setLogo(company.getLogo());
        if (company.getBusinessLicense() != null) existingCompany.setBusinessLicense(company.getBusinessLicense());
        if (company.getStatus() != null) existingCompany.setStatus(company.getStatus());
        return companyRepository.save(existingCompany);
    }

    public Company updateStatus(Integer id, Integer status) {
        Company company = getCompanyById(id);
        company.setStatus(status);
        return companyRepository.save(company);
    }

    public void deleteCompany(Integer id) {
        if (!companyRepository.existsById(id)) {
            throw new RuntimeException("企业不存在");
        }
        companyRepository.deleteById(id);
    }

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public List<Company> getPendingAudit() {
        return companyRepository.findByAuditStatus(0);
    }

    public Company auditCompany(Integer id, Integer auditStatus, String auditRemark) {
        Company company = getCompanyById(id);
        company.setAuditStatus(auditStatus);
        if (auditRemark != null) {
            company.setAuditRemark(auditRemark);
        }
        if (Integer.valueOf(1).equals(auditStatus)) {
            company.setStatus(1);
        }
        return companyRepository.save(company);
    }
}
