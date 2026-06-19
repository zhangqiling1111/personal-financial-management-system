package com.finance.domain.factory;

import com.finance.domain.model.Account;
import com.finance.domain.model.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * 账户工厂（工厂模式）
 */
@Component
public class AccountFactory {
    private static final Pattern CARD_NUMBER_PATTERN = Pattern.compile("^\\d{16,19}$");

    /**
     * 创建账户
     * @param type 账户类型
     * @param name 账户名称
     * @param user 用户
     * @param bankName 银行名称（可选）
     * @param cardNumber 卡号（可选）
     * @return 账户对象
     */
    public Account createAccount(Account.AccountType type, String name, User user, 
                                 String bankName, String cardNumber) {
        Account account = new Account();
        account.setName(name);
        account.setType(type);
        account.setUser(user);
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(Account.AccountStatus.ACTIVE);

        // 根据类型设置特定属性
        switch (type) {
            case BANK_CARD:
                if (cardNumber != null && !cardNumber.isEmpty()) {
                    if (!CARD_NUMBER_PATTERN.matcher(cardNumber).matches()) {
                        throw new IllegalArgumentException("银行卡号格式不正确");
                    }
                    account.setCardNumber(cardNumber);
                }
                if (bankName != null && !bankName.isEmpty()) {
                    account.setBankName(bankName);
                }
                break;
            case CASH:
                // 现金账户不需要额外验证
                break;
            case E_WALLET:
                // 电子钱包账户
                break;
            case INVESTMENT:
                // 投资账户
                break;
        }

        return account;
    }
}

