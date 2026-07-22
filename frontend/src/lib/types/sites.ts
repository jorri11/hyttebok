export type Site = {
	domain: string;
	displayName: string;
	id: string;
	createdAt: EpochTimeStamp;
	siteVisits?: [number, number, number, number, number, number, number];
};
