package com.project.shopapp.Services;

import com.project.shopapp.dtos.OrderDetailDTO;
import com.project.shopapp.exceptions.DataNotFoundException;
import com.project.shopapp.models.OrderDetail;

import java.util.List;

public interface IOrderDetailService {
    OrderDetail createOrderDetail(OrderDetailDTO newOrderDetailDTO) throws Exception;

    OrderDetail getOrderDetail(Long id) throws DataNotFoundException;

    OrderDetail updateOrderDetail(Long id,OrderDetailDTO newOrderDetailData) throws DataNotFoundException;

    void deleteById(Long id);
    //xóa cứng thay vì xóa mềm
    List<OrderDetail> findByOrderId(Long orderId);

    List<OrderDetail> saveAll(List<OrderDetail> orderDetails);
}
