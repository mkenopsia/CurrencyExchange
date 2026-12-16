package com.example.service;

import com.example.dao.CurrencyDao;
import com.example.model.Currency;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class CurrencyPairResolver {
    private static final int CURRENCY_CODE_LENGTH = 3;

    private final CurrencyDao currencyDao;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CurrencyPairResolver(CurrencyDao currencyDao) {
        this.currencyDao = currencyDao;
    }

    public Currency resolveBase(String pairCode) throws JsonProcessingException {
        return resolve(pairCode, 0);
    }

    public Currency resolveTarget(String pairCode) throws JsonProcessingException {
        return resolve(pairCode, CURRENCY_CODE_LENGTH);
    }

    public int resolveBaseId(String pairCode) throws JsonProcessingException {
        return resolveBase(pairCode).getId();
    }

    public int resolveTargetId(String pairCode) throws JsonProcessingException {
        return resolveTarget(pairCode).getId();
    }

    private Currency resolve(String pairCode, int offset) throws JsonProcessingException {
        String code = pairCode.substring(offset, offset + CURRENCY_CODE_LENGTH);
        return objectMapper.readValue(currencyDao.getCurrency(code), Currency.class);
    }
}