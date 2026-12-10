INSERT INTO public.training_types (id,"name") VALUES
	 ('2ab2e67b-cda5-4786-a100-d483415d10c2'::uuid,'Fitness'),
	 ('19c45a81-1a1a-49ed-8a2f-94c18a71de36'::uuid,'Yoga'),
	 ('6e5784ae-b1d5-43b9-a8b3-5ba28056b427'::uuid,'Zumba'),
	 ('3a2b8996-7aab-4ec1-8e6b-0f92c4bff118'::uuid,'Stretching'),
	 ('fddf9a43-8a6b-4765-8e9a-3cf0dadf7232'::uuid,'Resistance');

INSERT INTO public.users (id,first_name,last_name,username,"password",is_active) VALUES
	 ('bbd812e6-e559-42b4-8f4e-53fff6cefddd'::uuid,'Felipito','Perez','Felipito.Perez','a7Kd9Lm2Px',true),
	 ('bf23e847-9bc5-4d2b-9abc-d4671991aebe'::uuid,'Juancho','Lopez','Juancho.Lopez','R4wN8qT6bZ',true),
	 ('4443e807-524f-4d26-9642-a52a14899a4e'::uuid,'Fulanita','Garcia','Fulanita.Garcia','m3Yp7Hv9Ls',true),
	 ('5d418e29-7599-45fa-9306-b6ed6d25d2a5'::uuid,'Juanita','Gomez','Juanita.Gomez','X8cD2kR5nW',true),
	 ('946fe778-7f22-49ac-b476-e9c23f765876'::uuid,'Pepito','Torres','Pepito.Torres','b6Jt4Qa8Mz',false),
	 ('4d00d5cd-94ec-4f9f-ad77-baf07356184b'::uuid,'Menganita','Rojas','Menganita.Rojas','P9vF3sL7eK',true),
	 ('444a1bcf-1b2e-4f53-bfb3-66410050a56e'::uuid,'Fulanito','Garcia','Fulanito.Garcia','h2Wn8Cx4Yr',true),
	 ('8c2d70d1-e599-4c8a-a8f3-36fa03d49d72'::uuid,'Juanita','Gomez','Juanita.Gomez1','T5gM9uB3qV',true),
	 ('74884d1f-d440-4b32-89ee-673f89147c03'::uuid,'Sutanito','Diaz','Sutanito.Diaz','z8Ew2Np6As',true),
	 ('1e9060ad-d9cd-4a09-8fdf-6961393ab8ce'::uuid,'Panchita','Ruiz','Panchita.Ruiz','K3rH7dX9jC',false);

INSERT INTO public.trainees (id,date_of_birth,address,user_id) VALUES
	 ('3d9d82cd-0c5a-4343-8831-59bda3e3c769'::uuid,'2000-05-15','Armenia','bbd812e6-e559-42b4-8f4e-53fff6cefddd'::uuid),
	 ('5a30631f-0a7f-4443-bfd3-8cae1eafcc79'::uuid,'1998-08-20','Calarca','bf23e847-9bc5-4d2b-9abc-d4671991aebe'::uuid),
	 ('1e1508f7-1840-4a5f-9758-2c0c246842d6'::uuid,'2002-03-10','Pereira','4443e807-524f-4d26-9642-a52a14899a4e'::uuid),
	 ('e8c2e664-1429-4743-b82e-8477732d50f8'::uuid,'2001-11-25','Armenia','5d418e29-7599-45fa-9306-b6ed6d25d2a5'::uuid),
	 ('4e7d56ea-213b-4102-9e85-d3c68518aa3e'::uuid,'1999-07-12','Circasia','946fe778-7f22-49ac-b476-e9c23f765876'::uuid),
	 ('4f5f5764-a95c-4995-93d0-699446b3cbef'::uuid,NULL,NULL,'4d00d5cd-94ec-4f9f-ad77-baf07356184b'::uuid);

INSERT INTO public.trainers (id,specialization_id,user_id) VALUES
	 ('8a57e94f-68e6-4c4d-ae04-360bd8611d8d'::uuid,'2ab2e67b-cda5-4786-a100-d483415d10c2'::uuid,'444a1bcf-1b2e-4f53-bfb3-66410050a56e'::uuid),
	 ('16ed5b15-f488-4a66-a96b-ae8ad3329637'::uuid,'19c45a81-1a1a-49ed-8a2f-94c18a71de36'::uuid,'8c2d70d1-e599-4c8a-a8f3-36fa03d49d72'::uuid),
	 ('debc39bf-fe0f-4178-b256-6a345bf1bb1c'::uuid,'6e5784ae-b1d5-43b9-a8b3-5ba28056b427'::uuid,'74884d1f-d440-4b32-89ee-673f89147c03'::uuid),
	 ('125f729b-1917-4d77-aa6a-a1936ce155ef'::uuid,'3a2b8996-7aab-4ec1-8e6b-0f92c4bff118'::uuid,'1e9060ad-d9cd-4a09-8fdf-6961393ab8ce'::uuid);

INSERT INTO public.trainings (id,trainee_id,trainer_id,training_name,training_type_id,training_date,training_duration) VALUES
	 ('bdf776b6-d06e-426b-b5a0-f9bcb272df6d'::uuid,'3d9d82cd-0c5a-4343-8831-59bda3e3c769'::uuid,'8a57e94f-68e6-4c4d-ae04-360bd8611d8d'::uuid,'Fitness session','2ab2e67b-cda5-4786-a100-d483415d10c2'::uuid,'2026-11-25 08:00:00',60),
	 ('2d91599b-ab75-4719-81c1-5dae3a019df4'::uuid,'1e1508f7-1840-4a5f-9758-2c0c246842d6'::uuid,'16ed5b15-f488-4a66-a96b-ae8ad3329637'::uuid,'Yoga session','19c45a81-1a1a-49ed-8a2f-94c18a71de36'::uuid,'2026-11-26 10:00:00',45),
	 ('eb2e78cd-68c6-4425-bce5-5a5e359dc2bb'::uuid,'e8c2e664-1429-4743-b82e-8477732d50f8'::uuid,'debc39bf-fe0f-4178-b256-6a345bf1bb1c'::uuid,'Zumba class','6e5784ae-b1d5-43b9-a8b3-5ba28056b427'::uuid,'2026-11-27 16:00:00',60);
