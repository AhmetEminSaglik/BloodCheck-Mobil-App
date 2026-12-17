package com.ahmeteminsaglik.ws.utility.validator;

import com.ahmeteminsaglik.ws.model.enums.EnumInputName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ahmeteminsaglik.ws.utility.result.ErrorResult;
import com.ahmeteminsaglik.ws.utility.result.Result;
import com.ahmeteminsaglik.ws.utility.result.SuccessResult;

public class LengthValidator {
    private static final Logger log = LoggerFactory.getLogger(LengthValidator.class);

    public static Result isLengthValid(EnumInputName enumInputName, String input, int minLength, int maxLength) {
        final String inputName = enumInputName.getName();
        String errMsg;
        if (input == null) {
            errMsg = "Data is null";
            log.debug(errMsg);
            return new ErrorResult(errMsg);
        }

        if (input.length() < minLength) {
            errMsg = inputName + " length must be min " + minLength;
            log.debug(errMsg);
            return new ErrorResult(errMsg);
        }
        if (input.length() > maxLength) {
            errMsg = inputName + " length must be max " + maxLength;
            log.debug(errMsg);
            return new ErrorResult(errMsg);
        }
        return new SuccessResult(inputName + " length is valid");
    }
}
