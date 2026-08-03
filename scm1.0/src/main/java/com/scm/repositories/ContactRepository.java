package com.scm.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.scm.entities.Contact;
import com.scm.entities.User;

@Repository
public interface ContactRepository extends JpaRepository<Contact, String> {

    public Page<Contact> findByUser(User user, Pageable pageable);

    //Custome query method
    @Query("SELECT c FROM contacts c WHERE c.user.id = :userId")
    public List<Contact> findByUserId(@Param("userId")String userId);

    Page<Contact> findByNameContaining(User user, String namekeyword, Pageable pageable);

    Page<Contact> findByEmailContaining(User user, String emailkeyword, Pageable pageable);

    Page<Contact> findByPhoneNumberContaining(User user, String phonekeyword, Pageable pageable);

}
