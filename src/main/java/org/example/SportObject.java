package org.example;

public class SportObject {
    private final int registryNumber;
    private final String name;
    private final String region;
    private final String fullAddress;
    private final String registrationDate;

    public SportObject(int registryNumber, String name, String region, String fullAddress, String registrationDate) {
        this.registryNumber = registryNumber;
        this.name = name;
        this.region = region;
        this.fullAddress = fullAddress;
        this.registrationDate = registrationDate;
    }

    public int getRegistryNumber() {
        return registryNumber;
    }

    public String getName() {
        return name;
    }

    public String getRegion() {
        return region;
    }

    public String getFullAddress() {
        return fullAddress;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }
}
//заменить на рекорд
