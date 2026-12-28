package com.reactive.bootcamp.technology.infrastructure.adapters.persistenceadapter.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

@Table("technology_capacity")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TechnologyCapacityEntity {

    @Id
    private Long id;
    private Long technologyId;
    private Long capacityId;
    @ReadOnlyProperty
    private String technologyName;
    @ReadOnlyProperty
    private String technologyDescription;
}