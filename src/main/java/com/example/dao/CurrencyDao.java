package com.example.dao;

import com.example.model.Currency;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CurrencyDao {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/currency";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "123123";

    private ObjectMapper objectMapper = new ObjectMapper();

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Postgres Driver not found");
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public void save(String code, String name, String sign) throws IOException {
        String sql = "INSERT INTO currencies (code, fullname, sign) VALUES(?, ?, ?);";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setString(1, code);
            statement.setString(2, name);
            statement.setString(3, sign);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Проблема с базой данных");
        }
    }

    public String getCurrency(String code) {
        List<Currency> currencyList = new ArrayList<>();

        String query;
        if (code.isEmpty()) {
            query = "SELECT * FROM currencies";
        } else {
            query = "SELECT * FROM currencies WHERE code = ?";
        }

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            if (!code.isEmpty()) {
                statement.setString(1, code);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Currency currency = new Currency();
                    currency.setId(resultSet.getInt("id"));
                    currency.setName(resultSet.getString("fullname"));
                    currency.setCode(resultSet.getString("code"));
                    currency.setSign(resultSet.getString("sign"));

                    currencyList.add(currency);
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if(currencyList.isEmpty())
                return "";
            if(currencyList.size() == 1)
                return objectMapper.writeValueAsString(currencyList.get(0));

            return objectMapper.writeValueAsString(currencyList);
        } catch (SQLException e) {
            throw new RuntimeException("Error executing query", e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public String getCurrencyById(int id) {
        String sql = "SELECT * FROM currencies where id = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            Currency currency = new Currency();

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    currency.setId(resultSet.getInt("id"));
                    currency.setName(resultSet.getString("fullname"));
                    currency.setCode(resultSet.getString("code"));
                    currency.setSign(resultSet.getString("sign"));
                }

                return objectMapper.writeValueAsString(currency);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error executing query", e);
        }
    }
}
