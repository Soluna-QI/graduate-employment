package com.employment.service;

import com.employment.dto.PositionDTO;
import com.employment.entity.Company;
import com.employment.entity.Position;
import com.employment.repository.CompanyRepository;
import com.employment.repository.PositionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PositionService {

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private CompanyRepository companyRepository;

    // Create a position
    public Position createPosition(Position position) {
        return positionRepository.save(position);
    }

    // List all positions enriched with company names
    public List<PositionDTO> getAllPositionsWithCompany() {
        return searchPositions(null, null, null);
    }

    // Search positions by keyword, location, and job type
    public List<PositionDTO> searchPositions(String keyword, String location, String jobType) {
        List<Position> positions = positionRepository.findAll();
        List<Company> companies = companyRepository.findAll();

        System.out.println("搜索前职位总数: " + positions.size());

        // Apply filters
        if (keyword != null && !keyword.trim().isEmpty()) {
            String keywordLower = keyword.trim().toLowerCase();
            positions = positions.stream()
                    .filter(p -> (p.getPositionName() != null && p.getPositionName().toLowerCase().contains(keywordLower)) ||
                                 (p.getDescription() != null && p.getDescription().toLowerCase().contains(keywordLower)))
                    .collect(Collectors.toList());
        }

        if (location != null && !location.trim().isEmpty()) {
            String locationLower = location.trim().toLowerCase();
            positions = positions.stream()
                    .filter(p -> p.getLocation() != null && p.getLocation().toLowerCase().contains(locationLower))
                    .collect(Collectors.toList());
        }

        if (jobType != null && !jobType.trim().isEmpty()) {
            String jobTypeTrimmed = jobType.trim();
            positions = positions.stream()
                    .filter(p -> jobTypeTrimmed.equals(p.getJobType()))
                    .collect(Collectors.toList());
        }

        System.out.println("过滤后职位数量: " + positions.size());

        // Build company ID -> name lookup map
        Map<Integer, String> companyMap = companies.stream()
                .collect(Collectors.toMap(Company::getId, Company::getCompanyName));

        // Convert to DTOs with company_name populated
        List<PositionDTO> dtoList = new ArrayList<>();
        for (Position position : positions) {
            PositionDTO dto = convertToDTO(position);
            dto.setCompanyName(companyMap.get(position.getCompanyId()));
            dtoList.add(dto);
        }

        return dtoList;
    }

    // List raw Position entities
    public List<Position> getAllPositions() {
        return positionRepository.findAll();
    }

    // Map Position entity to PositionDTO
    private PositionDTO convertToDTO(Position position) {
        PositionDTO dto = new PositionDTO();
        dto.setId(position.getId());
        dto.setCompanyId(position.getCompanyId());
        dto.setPositionName(position.getPositionName());
        dto.setJobType(position.getJobType());
        dto.setSalaryMin(position.getSalaryMin());
        dto.setSalaryMax(position.getSalaryMax());
        dto.setLocation(position.getLocation());
        dto.setRequirements(position.getRequirements());
        dto.setDescription(position.getDescription());
        dto.setRecruitNum(position.getRecruitNum());
        dto.setStatus(position.getStatus());
        dto.setCreateTime(position.getCreateTime());
        dto.setUpdateTime(position.getUpdateTime());
        return dto;
    }

    // Get Position by ID
    public Position getPositionById(Integer id) {
        return positionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("职位不存在"));
    }

    // Get PositionDTO with company name by ID
    public PositionDTO getPositionWithCompanyById(Integer id) {
        Position position = getPositionById(id);
        PositionDTO dto = convertToDTO(position);

        Company company = companyRepository.findById(position.getCompanyId())
                .orElse(null);
        if (company != null) {
            dto.setCompanyName(company.getCompanyName());
        }

        return dto;
    }

    // List positions by company ID
    public List<Position> getPositionsByCompanyId(Integer companyId) {
        return positionRepository.findByCompanyId(companyId);
    }

    // Update a position
    public Position updatePosition(Integer id, Position position) {
        Position existingPosition = getPositionById(id);
        if (position.getPositionName() != null) existingPosition.setPositionName(position.getPositionName());
        if (position.getJobType() != null) existingPosition.setJobType(position.getJobType());
        if (position.getSalaryMin() != null) existingPosition.setSalaryMin(position.getSalaryMin());
        if (position.getSalaryMax() != null) existingPosition.setSalaryMax(position.getSalaryMax());
        if (position.getLocation() != null) existingPosition.setLocation(position.getLocation());
        if (position.getRequirements() != null) existingPosition.setRequirements(position.getRequirements());
        if (position.getDescription() != null) existingPosition.setDescription(position.getDescription());
        if (position.getRecruitNum() != null) existingPosition.setRecruitNum(position.getRecruitNum());
        if (position.getStatus() != null) existingPosition.setStatus(position.getStatus());
        return positionRepository.save(existingPosition);
    }

    // Delete a position
    public void deletePosition(Integer id) {
        positionRepository.deleteById(id);
    }
}
