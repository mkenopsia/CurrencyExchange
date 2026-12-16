package com.example.controller;

import com.example.dao.CurrencyDao;
import com.example.dao.ExchangeDao;
import com.example.model.*;
import com.example.utils.CheckUtils;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/exchange")
public class EvaluateExchangeServlet extends HttpServlet {
    private static final String BASE_CURRENCY = "USD";

    private ObjectMapper objectMapper = new ObjectMapper();
    private CurrencyDao currencyDao = new CurrencyDao();
    private ExchangeDao exchangeDao = new ExchangeDao();
    private CheckUtils checkUtils = new CheckUtils();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String base = req.getParameter("from");
        String target = req.getParameter("to");
        double amount = Double.parseDouble(req.getParameter("amount"));

        Currency baseCurrency, targetCurrency;

        try {
            baseCurrency = objectMapper.readValue(currencyDao.getCurrency(base), Currency.class);
            targetCurrency = objectMapper.readValue(currencyDao.getCurrency(target), Currency.class);
        } catch (JsonParseException e) {
            checkUtils.sendErrorResponse(resp, HttpServletResponse.SC_BAD_REQUEST, "Одной из валют нет в базе данных");
            return;
        }

        ExchangeResult exchangeResult = new ExchangeResult();
        exchangeResult.setBaseCurrency(baseCurrency);
        exchangeResult.setTargetCurrency(targetCurrency);
        exchangeResult.setAmount(amount);

        calculateRates(exchangeResult, base, target, amount, baseCurrency, targetCurrency);

        try {
            resp.getWriter().write(objectMapper.writeValueAsString(exchangeResult));
        } catch (IOException e) {
            throw new RuntimeException("Error writing response", e);
        }
    }

    private void calculateRates(ExchangeResult result, String base, String target, double amount,
                                Currency baseCurrency, Currency targetCurrency) throws IOException {
        if (isDirectPair(baseCurrency, targetCurrency)) {
            setDirectPairRates(result, base, target);
        } else if (isReversePair(baseCurrency, targetCurrency)) {
            setReversePairRates(result, amount);
        } else {
            setCrossPairRates(result, base, target, amount);
        }
    }

    private boolean isDirectPair(Currency baseCurrency, Currency targetCurrency) {
        return exchangeDao.existsPair(baseCurrency.getId(), targetCurrency.getId());
    }

    private boolean isReversePair(Currency baseCurrency, Currency targetCurrency) {
        return exchangeDao.existsPair(targetCurrency.getId(), baseCurrency.getId());
    }

    private void setDirectPairRates(ExchangeResult result, String base, String target) throws IOException {
        double rate = getExchangeRate(base + target);
        result.setRate(rate);
        result.setConvertedAmount(result.getRate() * result.getAmount());
    }

    private void setReversePairRates(ExchangeResult result, double amount) {
        result.setRate(0);
        result.setConvertedAmount(amount / result.getRate());
    }

    private void setCrossPairRates(ExchangeResult result, String base, String target, double amount) throws IOException {
        double baseToUSD = getExchangeRate(base + BASE_CURRENCY);
        double usdToTarget = getExchangeRate(BASE_CURRENCY + target);
        double crossResult = baseToUSD * amount;
        double rate = crossResult / amount;
        result.setRate(rate);
        result.setConvertedAmount(crossResult * usdToTarget);
    }

    private double getExchangeRate(String pair) throws IOException {
        return objectMapper.readValue(exchangeDao.getExchange(pair), Exchange.class).getRate();
    }
}
