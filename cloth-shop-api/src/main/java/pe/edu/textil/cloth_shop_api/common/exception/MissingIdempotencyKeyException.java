package pe.edu.textil.cloth_shop_api.common.exception;

public class MissingIdempotencyKeyException extends RuntimeException{
        public MissingIdempotencyKeyException(){
            super("La cabecera Idempotency-key es obligatoria. ");
        }
    }
