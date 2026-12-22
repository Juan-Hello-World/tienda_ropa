package pe.edu.textil.cloth_shop_api.notifications.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import pe.edu.textil.cloth_shop_api.notifications.event.OrderCreatedEvent;
import pe.edu.textil.cloth_shop_api.notifications.event.OrderStatusChangedEvent;
import pe.edu.textil.cloth_shop_api.notifications.service.EmailService;
import pe.edu.textil.cloth_shop_api.orders.entity.OrderStatus;
import pe.edu.textil.cloth_shop_api.orders.entity.PaymentMethod;

@Component
@RequiredArgsConstructor
public class OrderNotificationListener {

    private final EmailService emailService;

    @Async("taskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCreated(OrderCreatedEvent event) {
        if (event.paymentMethod() == PaymentMethod.YAPE || event.paymentMethod() == PaymentMethod.PLIN) {
            String extra = event.yapeApprovalCode() != null
                    ? "\nCódigo de seguridad Yape: " + event.yapeApprovalCode()
                    : "";
            emailService.sendEmail(
                    emailService.getAdminEmail(),
                    "Nuevo pedido pendiente (" + event.paymentMethod() + ") - S/ " + event.total(),
                    "Cliente: " + event.customerName()
                            + "\nPedido ID: " + event.orderId()
                            + "\nTotal: S/ " + event.total()
                            + extra
                            + "\n\nIngresa al panel /admin para verificar el abono y aprobarlo."
            );
        }

        if (event.customerEmail() != null && !event.customerEmail().isBlank()) {
            emailService.sendEmail(
                    event.customerEmail(),
                    "Recibimos tu pedido #" + event.orderId().toString().substring(0, 8),
                    "Hola " + event.customerName() + ",\n\n"
                            + "Tu pedido por S/ " + event.total() + " fue registrado (" + event.paymentMethod() + ").\n"
                            + "Te avisaremos por este medio cuando se confirme tu pago."
            );
        }
    }

    @Async("taskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        if (event.customerEmail() == null || event.customerEmail().isBlank()) {
            return;
        }
        String estadoTexto = event.newStatus() == OrderStatus.PAID
                ? "ha sido APROBADO y confirmado"
                : "ha sido CANCELADO";
        emailService.sendEmail(
                event.customerEmail(),
                "Actualización de tu pedido #" + event.orderId().toString().substring(0, 8),
                "Hola " + event.customerName() + ",\n\n"
                        + "Tu pedido por S/ " + event.total() + " " + estadoTexto + "."
        );
    }
}