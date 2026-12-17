package com.ahmeteminsaglik.ws.utility.exception.response;

import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import org.springframework.http.HttpStatus;

public class InvalidRequestedBloodResultDateException extends ApiRequestException {
    public InvalidRequestedBloodResultDateException(int time) {
        super(HttpStatus.BAD_REQUEST, time + " minute is not an available date. You can retrieve at most 6 months of data.");
    }
}
