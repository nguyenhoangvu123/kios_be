package com.cona.pos.mapper;

import com.cona.pos.common.OrderStatus;
import com.cona.pos.common.OrderType;
import com.cona.pos.common.PaymentMethod;
import com.cona.pos.common.PaymentStatus;
import com.cona.pos.dto.request.CreateOrderRequest;
import com.cona.pos.dto.request.OrderItemRequest;
import com.cona.pos.dto.response.OrderItemResponse;
import com.cona.pos.dto.response.OrderResponse;
import com.cona.pos.entity.Order;
import com.cona.pos.entity.OrderItem;
import java.time.Instant;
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
public class OrderMapperImpl implements OrderMapper {

    @Override
    public Order toEntity(CreateOrderRequest request) {
        if ( request == null ) {
            return null;
        }

        Order.OrderBuilder order = Order.builder();

        order.customerName( request.customerName() );
        order.table( request.table() );
        order.orderType( request.orderType() );
        order.total( request.total() );
        order.paymentMethod( request.paymentMethod() );

        return order.build();
    }

    @Override
    public OrderItem toItemEntity(OrderItemRequest request) {
        if ( request == null ) {
            return null;
        }

        OrderItem.OrderItemBuilder orderItem = OrderItem.builder();

        orderItem.productId( request.id() );
        orderItem.name( request.name() );
        orderItem.price( request.price() );
        orderItem.quantity( request.quantity() );
        orderItem.note( request.note() );

        return orderItem.build();
    }

    @Override
    public List<OrderItem> toItemEntities(List<OrderItemRequest> requests) {
        if ( requests == null ) {
            return null;
        }

        List<OrderItem> list = new ArrayList<OrderItem>( requests.size() );
        for ( OrderItemRequest orderItemRequest : requests ) {
            list.add( toItemEntity( orderItemRequest ) );
        }

        return list;
    }

    @Override
    public OrderItemResponse toItemResponse(OrderItem item) {
        if ( item == null ) {
            return null;
        }

        String id = null;
        String name = null;
        long price = 0L;
        int quantity = 0;
        String note = null;

        id = item.getProductId();
        name = item.getName();
        price = item.getPrice();
        quantity = item.getQuantity();
        note = item.getNote();

        OrderItemResponse orderItemResponse = new OrderItemResponse( id, name, price, quantity, note );

        return orderItemResponse;
    }

    @Override
    public OrderResponse toResponse(Order order) {
        if ( order == null ) {
            return null;
        }

        String id = null;
        String customerName = null;
        String table = null;
        OrderType orderType = null;
        List<OrderItemResponse> items = null;
        long total = 0L;
        OrderStatus orderStatus = null;
        PaymentStatus paymentStatus = null;
        PaymentMethod paymentMethod = null;
        Instant createdAt = null;

        id = order.getId();
        customerName = order.getCustomerName();
        table = order.getTable();
        orderType = order.getOrderType();
        items = orderItemListToOrderItemResponseList( order.getItems() );
        total = order.getTotal();
        orderStatus = order.getOrderStatus();
        paymentStatus = order.getPaymentStatus();
        paymentMethod = order.getPaymentMethod();
        createdAt = order.getCreatedAt();

        OrderResponse orderResponse = new OrderResponse( id, customerName, table, orderType, items, total, orderStatus, paymentStatus, paymentMethod, createdAt );

        return orderResponse;
    }

    @Override
    public List<OrderResponse> toResponseList(List<Order> orders) {
        if ( orders == null ) {
            return null;
        }

        List<OrderResponse> list = new ArrayList<OrderResponse>( orders.size() );
        for ( Order order : orders ) {
            list.add( toResponse( order ) );
        }

        return list;
    }

    protected List<OrderItemResponse> orderItemListToOrderItemResponseList(List<OrderItem> list) {
        if ( list == null ) {
            return null;
        }

        List<OrderItemResponse> list1 = new ArrayList<OrderItemResponse>( list.size() );
        for ( OrderItem orderItem : list ) {
            list1.add( toItemResponse( orderItem ) );
        }

        return list1;
    }
}
