export type PersonType = 'PHYSICAL' | 'LEGAL';

export interface Beneficiary {
  id?: string;
  lastName: string;
  firstName: string;
  rib: string;
  type: PersonType;
}
