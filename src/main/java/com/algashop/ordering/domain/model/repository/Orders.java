package com.algashop.ordering.domain.model.repository;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;

import java.time.Year;
import java.util.List;

public interface Orders extends Repository<Order, OrderId> {

    /** Orders placed in the given year, in UTC, whatever their current status. Includes those canceled afterwards. */
    List<Order> placedByCustomerInYear(CustomerId customerId, Year year);

}
