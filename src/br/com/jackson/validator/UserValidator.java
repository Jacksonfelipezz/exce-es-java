package br.com.jackson.validator;

import br.com.jackson.model.UserModel;

public class UserValidator {

    private UserValidator(){

    }

    public static void verifyModel(final UserModel model) throws ValidatorException {
        if (StringIsBlank(model.getName()))
            throw new ValidatorException("Informe um nome valido");
        if (model.getName().length() <= 1)
            throw new ValidatorException("O nome deve ter mais que 1 caracter");
        if (StringIsBlank(model.getName()))
            throw new ValidatorException("Informe um e-mail valido");
        if ((!model.getEmail().contains("@")) && (!model.getEmail().contains(".")))
            throw new ValidatorException("Informe um e-mail valido");
    }

    private static boolean StringIsBlank(final String value){
        return value == null || value.isBlank();
    }

}
