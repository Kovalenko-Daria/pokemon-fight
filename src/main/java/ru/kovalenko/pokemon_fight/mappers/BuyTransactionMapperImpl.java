package ru.kovalenko.pokemon_fight.mappers;

import org.springframework.stereotype.Component;
import ru.kovalenko.pokemon_fight.entities.BuyTransaction;
import ru.kovalenko.pokemon_fight.model.BuyTransactionDTO;

@Component
public class BuyTransactionMapperImpl implements BuyTransactionMapper {

    @Override
    public BuyTransaction buyTransactionDTOToBuyTransaction(BuyTransactionDTO buyTransactionDTO) {
        if (buyTransactionDTO == null) {
            return null;
        }
        BuyTransaction buyTransaction = new BuyTransaction();
        buyTransaction.setId(buyTransactionDTO.getId());
        buyTransaction.setPayAmt(buyTransactionDTO.getPayAmt());
        buyTransaction.setType(buyTransactionDTO.getType());
        return buyTransaction;
    }

    @Override
    public BuyTransactionDTO buyTransactionToBuyTransactionDTO(BuyTransaction buyTransaction) {
        if (buyTransaction == null) {
            return null;
        }
        BuyTransactionDTO buyTransactionDTO = new BuyTransactionDTO();
        buyTransactionDTO.setId(buyTransaction.getId());
        buyTransactionDTO.setPayAmt(buyTransaction.getPayAmt());
        buyTransactionDTO.setType(buyTransaction.getType());
        return buyTransactionDTO;
    }
}
