package io.sumit.mysuperapp.service;


import org.springframework.stereotype.Component;

@Component
public class SingletonPrinter {
    public void print() {
        System.out.println("This is a singleton printer: " + this.hashCode());
    }
}

