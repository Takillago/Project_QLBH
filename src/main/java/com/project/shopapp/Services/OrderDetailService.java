package com.project.shopapp.Services;

import com.project.shopapp.dtos.OrderDetailDTO;
import com.project.shopapp.exceptions.DataNotFoundException;
import com.project.shopapp.models.Order;
import com.project.shopapp.models.OrderDetail;
import com.project.shopapp.models.Product;
import com.project.shopapp.repositories.OrderDetailRepository;
import com.project.shopapp.repositories.OrderRepository;
import com.project.shopapp.repositories.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class OrderDetailService implements IOrderDetailService{
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderDetailRepository orderDetailRepository;

    @Override
    public OrderDetail createOrderDetail(OrderDetailDTO orderDetailDTO) throws Exception {
        //tìm xem orderId có tồn tại hay không
        Order order = orderRepository.findById(orderDetailDTO.getOrderId())
                .orElseThrow(()-> new DataNotFoundException
                        ("cant find order with id: " + orderDetailDTO.getOrderId()));
        //tìm xem productId có tồn tại hay không
        //tôi mua sản phẩm thì sản phẩm đó phải tồn tại thì mới đặt hàng được
        Product product = productRepository.findById(orderDetailDTO.getProductId())
                .orElseThrow(()-> new DataNotFoundException
                        ("cant find product with id: " + orderDetailDTO.getProductId()));
        //tạo một luồng bảng ánh xạ riêng để kiểm xoát việc ánh xạ
        OrderDetail orderDetail = OrderDetail.builder()
                .order(order)
                .product(product)
                .numberOfProducts(orderDetailDTO.getNumberOfProducts())
                .price(orderDetailDTO.getPrice())
                .totalMoney(orderDetailDTO.getTotalMoney())
                .color(orderDetailDTO.getColor())
                .build();
        //lưu vào DB
        return orderDetailRepository.save(orderDetail);
    }

    @Override
    public OrderDetail getOrderDetail(Long id) throws DataNotFoundException {
        return orderDetailRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("cant find orderDetail with id: " + id));
    }

    @Override
    public OrderDetail updateOrderDetail(Long id, OrderDetailDTO orderDetailDTO) throws DataNotFoundException {
        //tìm xem orderDetailId có tồn tại hay ko đã
        OrderDetail exitingOrderDetail = orderDetailRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("cant find order Detail with id: " + id));
        //tìm xem orderId có tồn tại hay ko thì mới update đc
        Order exitingOrder = orderRepository.findById(orderDetailDTO.getOrderId())
                .orElseThrow(() -> new DataNotFoundException("cant find order with id: " + id));
        //tìm xem productId có tồn tại hay ko sản phẩm đó phải tồn tại thì mới đặt hàng được
        Product exitingproduct = productRepository.findById(orderDetailDTO.getProductId())
                .orElseThrow(()-> new DataNotFoundException
                        ("cant find product with id: " + orderDetailDTO.getProductId()));
        //xét các giá trị
        exitingOrderDetail.setPrice(orderDetailDTO.getPrice());
        exitingOrderDetail.setNumberOfProducts(orderDetailDTO.getNumberOfProducts());
        exitingOrderDetail.setTotalMoney(orderDetailDTO.getTotalMoney());
        exitingOrderDetail.setColor(orderDetailDTO.getColor());
        exitingOrderDetail.setOrder(exitingOrder);
        exitingOrderDetail.setProduct(exitingproduct);
        return orderDetailRepository.save(exitingOrderDetail);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        orderDetailRepository.deleteById(id);
    }

    @Override
    public List<OrderDetail> findByOrderId(Long orderId) {
        return orderDetailRepository.findByOrderId(orderId);
    }

    @Override
    public List<OrderDetail> saveAll(List<OrderDetail> orderDetails) {
        return orderDetailRepository.saveAll(orderDetails);
    }
}
