package com.cona.pos.controller;

import com.cona.pos.dto.request.TableRequest;
import com.cona.pos.dto.response.TableResponse;
import com.cona.pos.entity.TableEntity;
import com.cona.pos.mapper.TableMapper;
import com.cona.pos.service.TableService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TableController.class)
@AutoConfigureMockMvc(addFilters = false)
class TableControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private TableService tableService;
    @MockBean
    private TableMapper tableMapper;

    @Test
    void getTables_returns200() throws Exception {
        TableEntity table = TableEntity.builder().id("t1").name("Bàn 1").build();
        when(tableService.getTables()).thenReturn(List.of(table));
        when(tableMapper.toResponseList(List.of(table))).thenReturn(List.of(new TableResponse("t1", "Bàn 1")));

        mockMvc.perform(get("/api/v1/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Bàn 1"));
    }

    @Test
    void createTable_success_returns201() throws Exception {
        TableEntity created = TableEntity.builder().id("t9").name("Bàn VIP").build();
        when(tableService.createTable(any(TableRequest.class))).thenReturn(created);
        when(tableMapper.toResponse(created)).thenReturn(new TableResponse("t9", "Bàn VIP"));

        mockMvc.perform(post("/api/v1/tables")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new TableRequest("Bàn VIP"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("t9"));
    }

    @Test
    void createTable_blankName_returns422() throws Exception {
        mockMvc.perform(post("/api/v1/tables")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new TableRequest(""))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void deleteTable_returns204() throws Exception {
        mockMvc.perform(delete("/api/v1/tables/t1"))
                .andExpect(status().isNoContent());
    }
}