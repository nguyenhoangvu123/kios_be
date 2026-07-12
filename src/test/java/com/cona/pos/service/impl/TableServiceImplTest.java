package com.cona.pos.service.impl;

import com.cona.pos.dto.request.TableRequest;
import com.cona.pos.entity.TableEntity;
import com.cona.pos.mapper.TableMapper;
import com.cona.pos.repository.TableRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TableServiceImplTest {

    @Mock
    private TableRepository tableRepository;
    @Mock
    private TableMapper tableMapper;

    @InjectMocks
    private TableServiceImpl tableService;

    @Test
    void getTables_returnsAll() {
        TableEntity table = TableEntity.builder().id("t1").name("Bàn 1").build();
        when(tableRepository.findAll()).thenReturn(List.of(table));

        assertThat(tableService.getTables()).containsExactly(table);
    }

    @Test
    void createTable_savesWithGeneratedId() {
        TableRequest request = new TableRequest("Bàn VIP");
        TableEntity mapped = TableEntity.builder().name("Bàn VIP").build();
        when(tableMapper.toEntity(request)).thenReturn(mapped);
        when(tableRepository.save(any(TableEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        TableEntity result = tableService.createTable(request);

        assertThat(result.getId()).isNotBlank();
        assertThat(result.getName()).isEqualTo("Bàn VIP");
    }

    @Test
    void deleteTable_notExists_doesNothing() {
        when(tableRepository.existsById("ghost")).thenReturn(false);

        tableService.deleteTable("ghost");

        verify(tableRepository, never()).deleteById(any());
    }
}