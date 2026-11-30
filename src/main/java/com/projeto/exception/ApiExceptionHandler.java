package com.projeto.exception;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.*;
import java.util.*;
@RestControllerAdvice public class ApiExceptionHandler {
    public record Erro(String message, Map<String,String> errors) {
    }
    @ExceptionHandler(BusinessException.class) ResponseEntity<Erro> business(BusinessException e) {
        return ResponseEntity.status(e.getStatus()).body(new Erro(e.getMessage(),Map.of()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<Erro> validation(MethodArgumentNotValidException e) {
        Map<String,String> errors=new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f->errors.putIfAbsent(f.getField(),f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new Erro("Confira os campos do formulário.",errors));
    }
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class) ResponseEntity<Erro> integrity() {
        return ResponseEntity.status(409).body(new Erro("Registro duplicado ou vinculado a outros dados.",Map.of()));
    }
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class) ResponseEntity<Erro> denied() {
        return ResponseEntity.status(403).body(new Erro("Você não tem permissão para esta operação.",Map.of()));
    }
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class) ResponseEntity<Erro> upload() {
        return ResponseEntity.badRequest().body(new Erro("A imagem deve ter no máximo 2 MB.",Map.of()));
    }
    @ExceptionHandler( {
        org.springframework.http.converter.HttpMessageNotReadableException.class, org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class, org.springframework.web.bind.MissingServletRequestParameterException.class
    }
    ) ResponseEntity<Erro> malformed() {
        return ResponseEntity.badRequest().body(new Erro("Dados inválidos. Confira números, datas e campos obrigatórios.",Map.of()));
    }
}
