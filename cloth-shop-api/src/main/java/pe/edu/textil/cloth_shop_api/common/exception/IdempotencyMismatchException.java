package pe.edu.textil.cloth_shop_api.common.exception;

public class IdempotencyMismatchException extends RuntimeException{
        public IdempotencyMismatchException(){
            super("La Idempotency-key ya fue usada con datos de pedidos diferentes.");
        }
    }
