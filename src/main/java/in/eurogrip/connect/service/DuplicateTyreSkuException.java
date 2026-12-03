package in.eurogrip.connect.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateTyreSkuException extends RuntimeException {

    public DuplicateTyreSkuException() {
        super("A tyre with this SKU already exists.");
    }
}
