//import type { ValidationAcceptor, ValidationChecks } from 'langium';
//import type { ExternalDslAstType, Person } from './generated/ast.js';
//import type { ExternalDslServices } from './external-dsl-module.js';

/**
 * Register custom validation checks.
 */
/*export function registerValidationChecks(services: ExternalDslServices) {
    const registry = services.validation.ValidationRegistry;
    const validator = services.validation.ExternalDslValidator;
    const checks: ValidationChecks<ExternalDslAstType> = {
        Person: validator.checkPersonStartsWithCapital
    };
    registry.register(checks, validator);
}*/

/**
 * Implementation of custom validations.
 */
/*export class ExternalDslValidator {

    checkPersonStartsWithCapital(person: Person, accept: ValidationAcceptor): void {
        if (person.name) {
            const firstChar = person.name.substring(0, 1);
            if (firstChar.toUpperCase() !== firstChar) {
                accept('warning', 'Person name should start with a capital.', { node: person, property: 'name' });
            }
        }
    }

}*/
