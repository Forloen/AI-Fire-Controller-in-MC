package com.aifc.client;

/**
 * Immutable 3D vector utility for fire control math.
 */
public record Vector3(double x, double y, double z) {

    public Vector3 add(Vector3 other) {
        return new Vector3(x + other.x, y + other.y, z + other.z);
    }

    public Vector3 subtract(Vector3 other) {
        return new Vector3(x - other.x, y - other.y, z - other.z);
    }

    public Vector3 multiply(double scalar) {
        return new Vector3(x * scalar, y * scalar, z * scalar);
    }

    public double dot(Vector3 other) {
        return x * other.x + y * other.y + z * other.z;
    }

    public double length() {
        return Math.sqrt(dot(this));
    }

    public Vector3 normalize() {
        double len = length();
        if (len < 1e-9) {
            return new Vector3(0, 0, 0);
        }
        return multiply(1.0 / len);
    }
}
