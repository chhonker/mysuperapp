package io.sumit.mysuperapp.service;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope("prototype")
@Component
public class PrototypePrinter {
    public void print() {
        // add to print statement object hashCode
        System.out.println("This is a prototype printer: "+this.hashCode());
    }
}
