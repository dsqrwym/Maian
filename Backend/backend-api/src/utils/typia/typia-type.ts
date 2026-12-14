import type { IValidation } from 'typia';

export type IRequestBodyValidator<T> =
  | IRequestBodyValidator.IAssert<T>
  | IRequestBodyValidator.IIs<T>
  | IRequestBodyValidator.IValidate<T>;
// eslint-disable-next-line @typescript-eslint/no-namespace -- 仅类型级声明合并（只含 interface，无运行时输出），用于挂载 IRequestBodyValidator.* 子类型
export namespace IRequestBodyValidator {
  export interface IAssert<T> {
    type: 'assert';
    assert: (input: T) => T;
  }
  export interface IIs<T> {
    type: 'is';
    is: (input: T) => boolean;
  }
  export interface IValidate<T> {
    type: 'validate';
    validate: (input: T) => IValidation<T>;
  }
}

export type IRequestQueryValidator<T> =
  | IRequestQueryValidator.IAssert<T>
  | IRequestQueryValidator.IIs<T>
  | IRequestQueryValidator.IValidate<T>;
// eslint-disable-next-line @typescript-eslint/no-namespace -- 仅类型级声明合并（只含 interface，无运行时输出），用于挂载 IRequestQueryValidator.* 子类型
export namespace IRequestQueryValidator {
  export interface IAssert<T> {
    type: 'assert';
    assert: (input: URLSearchParams) => T;
  }
  export interface IIs<T> {
    type: 'is';
    is: (input: URLSearchParams) => T | null;
  }
  export interface IValidate<T> {
    type: 'validate';
    validate: (input: URLSearchParams) => IValidation<T>;
  }
}
