package com.nawres.plm.service;

public class ChangeRequestNotFoundException extends RuntimeException {

    public ChangeRequestNotFoundException(Long id) {
        super("No change request with id " + id);
    }
}
