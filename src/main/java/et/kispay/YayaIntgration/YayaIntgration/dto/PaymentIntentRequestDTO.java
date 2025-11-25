package et.kispay.YayaIntgration.YayaIntgration.dto;

public class PaymentIntentRequestDTO {
    private String bankBic;
    private String bankAccount;
    private int amount;
    private String paymentReference;
    private String description;
    private boolean feeOnMerchant;
    private String returnUrl;
    private String callbackUrl;
    private MetaDataDTO metaData;


    public String getBankBic() {
        return bankBic;
    }

    public void setBankBic(String bankBic) {
        this.bankBic = bankBic;
    }

    public String getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isFeeOnMerchant() {
        return feeOnMerchant;
    }

    public void setFeeOnMerchant(boolean feeOnMerchant) {
        this.feeOnMerchant = feeOnMerchant;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public MetaDataDTO getMetaData() {
        return metaData;
    }

    public void setMetaData(MetaDataDTO metaData) {
        this.metaData = metaData;
    }
}