package pe.edu.textil.cloth_shop_api.orders.entity;

public enum OrderStatus {
    PENDING_PAYMENT,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELLED
}


//PENDING_PAYMENT: El cliente aún no paga la orden creada; Para Yape o Plin
//PAID: El cliente ya ha pagado y falta el envio del producto; Para tarjeta
//SHIPPED: El producto ha sido enviado al cliente   
//DELIVERED: El cliente ha recibido el producto
//CANCELLED: La orden ha sido cancelada por cliente o admin