/*
 * Copyright (c), Eclipse Foundation, Inc. and its licensors.
 *
 * All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Distribution License v1.0, which is available at
 * https://www.eclipse.org/org/documents/edl-v10.php
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package org.rosterleague.entities;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;


@Entity
@Table(name = "PERSISTENCE_ROSTER_LEAGUE")
public abstract class League implements Serializable {
    @Serial
    private static final long serialVersionUID = 5060910864394673463L;
    protected String id;
    protected String name;
    protected String sport;
    protected Collection<Team> teams = new ArrayList<>();
        
    @Id
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSport() {
        return sport;
    }

    public void setSport(String sport) {
        this.sport = sport;
    }

    // Roster League: the same team plays in several leagues (Champions League, UEFA Super Cup,
    // FIFA International Cup), so the original League 1-N Team relation became N-N.
    @ManyToMany
    @JoinTable(
        name="PERSISTENCE_ROSTER_LEAGUE_TEAM",
        joinColumns=
            @JoinColumn(name="LEAGUE_ID", referencedColumnName="ID"),
        inverseJoinColumns=
            @JoinColumn(name="TEAM_ID", referencedColumnName="ID")
    )
    public Collection<Team> getTeams() {
        return teams;
    }

    public void setTeams(Collection<Team> teams) {
        this.teams = teams;
    }
    
    public void addTeam(Team team) {
        this.getTeams().add(team);
    }
    
    public void dropTeam(Team team) {
        this.getTeams().remove(team);
    }
    
}
