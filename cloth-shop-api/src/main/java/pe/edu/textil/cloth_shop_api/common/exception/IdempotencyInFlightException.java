package pe.edu.textil.cloth_shop_api.common.exception;

public class IdempotencyInFlightException extends RuntimeException{
        public IdempotencyInFlightException(){
            super("Ya existe una solicitud en curso con esta misma Idempotency-Key.");
        }
    }
