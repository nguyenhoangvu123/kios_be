package com.cona.pos.service.impl;

import com.cona.pos.dto.request.TableRequest;
import com.cona.pos.entity.TableEntity;
import com.cona.pos.mapper.TableMapper;
import com.cona.pos.repository.TableRepository;
import com.cona.pos.service.TableService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TableServiceImpl implements TableService {

    private final TableRepository tableRepository;
    private final TableMapper tableMapper;

    @Override
    @Cacheable("tables")
    public List<TableEntity> getTables() {
        return tableRepository.findAll();
    }

    @Override
    @CacheEvict(cacheNames = "tables", allEntries = true)
    public TableEntity createTable(TableRequest request) {
        TableEntity table = tableMapper.toEntity(request);
        table.setId(UUID.randomUUID().toString());
        return tableRepository.save(table);
    }

    @Override
    @CacheEvict(cacheNames = "tables", allEntries = true)
    public void deleteTable(String id) {
        if (tableRepository.existsById(id)) {
            tableRepository.deleteById(id);
        }
    }
}