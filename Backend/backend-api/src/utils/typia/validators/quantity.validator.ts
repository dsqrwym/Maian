import type { tags } from 'typia';

/**
 * 数量：int32 范围内的正整数，最小 1，最大 1,000,000
 *
 * 注意：不要在此基础上再叠加 TagsUInt4（int32 + Minimum<0> + Maximum<2147483647>），
 * 否则会出现同 kind 重复 tag（Minimum/Maximum 各出现两次），typia 15 的 transform 会报错。
 */
export type TagsQuantity = number &
  tags.Type<'int32'> &
  tags.Minimum<1> &
  tags.Maximum<1000000>;
