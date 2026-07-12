package com.cona.pos.service;

import com.cona.pos.dto.request.TableRequest;
import com.cona.pos.entity.TableEntity;

import java.util.List;

public interface TableService {

    List<TableEntity> getTables();

    TableEntity createTable(TableRequest request);

    void deleteTable(String id);
}