-- Logout disposes the authenticated Java window. No persisted session table.
SET @actor=NULL;
SELECT @actor IS NULL AS signed_out;
