package com.cona.pos.mapper;

import com.cona.pos.dto.request.TableRequest;
import com.cona.pos.dto.response.TableResponse;
import com.cona.pos.entity.TableEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TableMapper {

    @Mapping(target = "id", ignore = true)
    TableEntity toEntity(TableRequest request);

    TableResponse toResponse(TableEntity table);

    List<TableResponse> toResponseList(List<TableEntity> tables);
}