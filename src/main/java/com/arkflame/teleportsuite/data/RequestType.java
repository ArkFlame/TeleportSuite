package com.arkflame.teleportsuite.data;

/**
 * Represents the type of a teleport request.
 */
public enum RequestType {
    /**
     * A standard /tpa request where the sender wants to go to the target.
     */
    TPA,
    /**
     * A /tpahere request where the sender wants the target to come to them.
     */
    TPA_HERE
}