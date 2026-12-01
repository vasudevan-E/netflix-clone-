package com.netflixclone.billing;

import jakarta.persistence.*;

@Entity
@Table(name = "plans")
public class Plan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "price_cents", nullable = false)
    private int priceCents;

    @Column(name = "max_resolution", nullable = false)
    private String maxResolution;

    @Column(name = "max_concurrent_streams", nullable = false)
    private int maxConcurrentStreams;

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getPriceCents() { return priceCents; }
    public String getMaxResolution() { return maxResolution; }
    public int getMaxConcurrentStreams() { return maxConcurrentStreams; }
}
