package com.cona.pos.mapper;

import com.cona.pos.dto.request.TableRequest;
import com.cona.pos.dto.response.TableResponse;
import com.cona.pos.entity.TableEntity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-12T21:02:58+0700",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.11 (Microsoft)"
)
@Component
public class TableMapperImpl implements TableMapper {

    @Override
    public TableEntity toEntity(TableRequest request) {
        if ( request == null ) {
            return null;
        }

        TableEntity.TableEntityBuilder tableEntity = TableEntity.builder();

        tableEntity.name( request.name() );

        return tableEntity.build();
    }

    @Override
    public TableResponse toResponse(TableEntity table) {
        if ( table == null ) {
            return null;
        }

        String id = null;
        String name = null;

        id = table.getId();
        name = table.getName();

        TableResponse tableResponse = new TableResponse( id, name );

        return tableResponse;
    }

    @Override
    public List<TableResponse> toResponseList(List<TableEntity> tables) {
        if ( tables == null ) {
            return null;
        }

        List<TableResponse> list = new ArrayList<TableResponse>( tables.size() );
        for ( TableEntity tableEntity : tables ) {
            list.add( toResponse( tableEntity ) );
        }

        return list;
    }
}
