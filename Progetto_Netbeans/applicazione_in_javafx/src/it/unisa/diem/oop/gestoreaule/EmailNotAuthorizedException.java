/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.oop.gestoreaule;

/**
 *
 * @author User
 */
public class EmailNotAuthorizedException extends Exception {

    /**
     * Creates a new instance of <code>EmailNotAuthorizedException</code>
     * without detail message.
     */
    public EmailNotAuthorizedException() {
    }

    /**
     * Constructs an instance of <code>EmailNotAuthorizedException</code> with
     * the specified detail message.
     *
     * @param msg the detail message.
     */
    public EmailNotAuthorizedException(String msg) {
        super(msg);
    }
}
