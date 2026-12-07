export type TransferType = 'NORMAL' | 'INSTANT';
export type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface Transfer {
  id: string;
  beneficiaryId: string;
  sourceRib: string;
  amount: number;
  description: string;
  date: string;
  type: TransferType;
  status: TransferStatus;
}

export interface NewTransfer {
  beneficiaryId: string;
  sourceRib: string;
  amount: number;
  description: string;
  type: TransferType;
}

export interface TransferEvent {
  payloadType: string;
  timestamp: string;
  sequenceNumber: number;
  payload: Record<string, unknown>;
}
