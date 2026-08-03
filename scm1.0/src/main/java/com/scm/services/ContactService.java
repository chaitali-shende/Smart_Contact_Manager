package com.scm.services;

import java.util.List;

import org.springframework.data.domain.Page;

import com.scm.entities.Contact;
import com.scm.entities.User;

public interface ContactService {

    public Contact save(Contact contact);
    public Contact update(Contact contact);
    public List<Contact> getAll();
    public Contact getById(String id);
    public void delete(String id);
    public List<Contact> getByUserId(String userId);

    public Page<Contact> searchByName(String nameKeyword, int size, int page, String sortBy, String order, User user);

    public Page<Contact> searchByEmail(String emailKeyword, int size, int page, String sortBy, String order, User user);

    public Page<Contact> searchByPhoneNumber(String phoneNumberKeyword, int size, int page, String sortBy,
        String order, User user);

    public Page<Contact> getByUser(User user, int page, int size, String sortField, String sortDirection);
}
