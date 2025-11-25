package io.sumit.mysuperapp.api;

import io.sumit.mysuperapp.entity.CaseDataEntity;
import io.sumit.mysuperapp.entity.CustomerProfileEntity;
import io.sumit.mysuperapp.repository.CaseDataRepository;
import io.sumit.mysuperapp.repository.CustomerProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class GraphqlController {

    @Autowired
    private CaseDataRepository caseDataRepository;

    @Autowired
    private CustomerProfileRepository customerProfileRepository;

    @QueryMapping
    public CaseDataEntity caseById(@Argument Long id) {
        return caseDataRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public CustomerProfileEntity customerById(@Argument Long id) {
        return customerProfileRepository.findById(id).orElse(null);
    }
}
