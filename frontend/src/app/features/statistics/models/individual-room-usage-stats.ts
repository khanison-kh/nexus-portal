export interface IndividualRoomUsageStats {
  roomId: number;
  roomName: string;
  roomType: string;
  totalSlots: number;
  usedSlots: number;
  usagePercentage: number;
}
